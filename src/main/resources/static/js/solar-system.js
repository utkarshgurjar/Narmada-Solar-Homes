document.addEventListener("DOMContentLoaded", () => {
  const prefersReduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  // Sunrise-to-night scroll gradient update
  if (!prefersReduced) {
    let ticking = false;
    const updateSky = () => {
      const maxScroll = Math.max(1, document.documentElement.scrollHeight - window.innerHeight);
      const progress = Math.min(1, Math.max(0, window.scrollY / maxScroll));
      document.documentElement.style.setProperty("--sky-progress", progress.toFixed(3));
      ticking = false;
    };
    window.addEventListener("scroll", () => {
      if (!ticking) {
        window.requestAnimationFrame(updateSky);
        ticking = true;
      }
    }, { passive: true });
    updateSky();
  }

  // Mobile nav drawer toggle
  const menuBtn = document.getElementById("mobileMenuToggle");
  const drawer = document.getElementById("mobileDrawer");
  if (menuBtn && drawer) {
    menuBtn.addEventListener("click", () => {
      const isOpen = drawer.classList.toggle("open");
      menuBtn.setAttribute("aria-expanded", String(isOpen));
    });
  }

  // Cost Break-up Modal for Planets and Plan Cards
  const modal = document.getElementById("planBreakupModal");
  const closeBtn = document.getElementById("closeBreakupModal");
  let lastTrigger = null;

  const setText = (id, value) => {
    const el = document.getElementById(id);
    if (el) el.textContent = value;
  };

  document.querySelectorAll("[data-plan-trigger]").forEach((btn) => {
    btn.addEventListener("click", () => {
      if (!modal) return;
      lastTrigger = btn;
      setText("modalPlanTitle", btn.dataset.planName || "");
      setText("modalPlanSizeBadge", (btn.dataset.planKw || "") + " kW");
      setText("modalPanels", btn.dataset.panels || btn.dataset.fallback);
      setText("modalInverter", btn.dataset.inverter || btn.dataset.fallback);
      setText("modalStructure", btn.dataset.structure || btn.dataset.fallback);
      setText("modalWiring", btn.dataset.wiring || btn.dataset.fallback);
      setText("modalInstallation", btn.dataset.installation || btn.dataset.fallback);
      setText("modalNetMetering", btn.dataset.netMetering || btn.dataset.fallback);
      setText("modalWarranty", btn.dataset.warranty || btn.dataset.fallback);
      setText("modalGrossPrice", btn.dataset.gross || "");
      setText("modalSubsidy", "-" + (btn.dataset.subsidy || ""));
      setText("modalNetCost", btn.dataset.net || "");

      modal.classList.add("open");
      modal.setAttribute("aria-hidden", "false");
      if (closeBtn) closeBtn.focus();
    });
  });

  const closeModal = () => {
    if (!modal) return;
    modal.classList.remove("open");
    modal.setAttribute("aria-hidden", "true");
    if (lastTrigger) lastTrigger.focus();
  };

  if (closeBtn) closeBtn.addEventListener("click", closeModal);
  if (modal) {
    modal.addEventListener("click", (e) => {
      if (e.target === modal) closeModal();
    });
    document.addEventListener("keydown", (e) => {
      if (e.key === "Escape" && modal.classList.contains("open")) {
        closeModal();
      }
    });
  }

  // Sun Dial Live Subsidy Calculator
  const calcRoot = document.getElementById("solarCalculatorRoot");
  if (calcRoot) {
    const tariff = parseFloat(calcRoot.dataset.tariff || "7") || 7;
    const unitsPerKw = parseInt(calcRoot.dataset.unitsPerKw || "120", 10) || 120;
    const customQuoteLabel = calcRoot.dataset.customQuote || "Custom quote after site visit";
    const yearsLabel = calcRoot.dataset.yearsLabel || "years";

    const priceMap = {};
    document.querySelectorAll("#planPriceData span").forEach((el) => {
      priceMap[parseInt(el.dataset.kw, 10)] = parseFloat(el.dataset.price);
    });

    const sizeInput = document.getElementById("calcSizeInput");
    const billInput = document.getElementById("calcBillInput");
    const unitsInput = document.getElementById("calcUnitsInput");
    const roofInput = document.getElementById("calcRoofInput");
    const sunOrb = document.getElementById("sunDialOrb");
    const roofWarn = document.getElementById("calcRoofWarning");

    const formatInr = (num) => {
      const n = Math.round(num);
      const s = Math.abs(n).toString();
      if (s.length <= 3) return (n < 0 ? "-₹" : "₹") + s;
      const last3 = s.slice(-3);
      const rest = s.slice(0, -3).replace(/\B(?=(\d{2})+(?!\d))/g, ",");
      return (n < 0 ? "-₹" : "₹") + rest + "," + last3;
    };

    const computeSubsidy = (kw) => {
      return Math.min(kw, 2) * 30000 + Math.min(Math.max(kw - 2, 0), 1) * 18000;
    };

    const updateSunOrb = (kw) => {
      if (!sunOrb) return;
      const px = 76 + kw * 11;
      const glow = 24 + kw * 6;
      sunOrb.style.width = px + "px";
      sunOrb.style.height = px + "px";
      sunOrb.style.boxShadow = `0 0 ${glow}px rgba(253, 184, 19, 0.72), 0 0 ${glow * 2}px rgba(249, 115, 22, 0.35)`;
      setText("sunDialKwText", kw + " kW");
    };

    const recalculate = (autoPickRecommended) => {
      const billVal = parseFloat(billInput?.value || "0") || 0;
      const unitsVal = parseFloat(unitsInput?.value || "0") || 0;
      const roofVal = parseFloat(roofInput?.value || "0") || 0;

      const inferredUnits = unitsVal > 0 ? unitsVal : (billVal > 0 ? billVal / tariff : 0);
      const consumptionKw = inferredUnits > 0 ? Math.max(1, Math.ceil(inferredUnits / unitsPerKw)) : 3;

      let recommendedKw = Math.min(consumptionKw, 10);
      let constrained = false;
      if (roofVal > 0) {
        const maxRoofKw = Math.floor(roofVal / 10);
        if (maxRoofKw === 0) {
          recommendedKw = 1;
          constrained = true;
        } else if (consumptionKw > maxRoofKw) {
          recommendedKw = maxRoofKw;
          constrained = true;
        }
      }

      if (autoPickRecommended && sizeInput) {
        sizeInput.value = String(Math.min(Math.max(recommendedKw, 1), 10));
      }

      const selectedKw = parseInt(sizeInput?.value || "3", 10) || 3;
      updateSunOrb(selectedKw);

      const subsidy = computeSubsidy(selectedKw);
      const gross = priceMap[selectedKw] ?? null;
      const net = gross !== null ? Math.max(0, gross - subsidy) : null;
      const estUnits = selectedKw * unitsPerKw;
      const estMonthlySavings = Math.round(estUnits * tariff);
      const estAnnualSavings = estMonthlySavings * 12;
      const payback = (net !== null && estAnnualSavings > 0) ? (net / estAnnualSavings).toFixed(1) : null;

      if (roofWarn) roofWarn.style.display = constrained ? "" : "none";
      setText("outRecommendedKw", recommendedKw + " kW");
      setText("outIndicativePrice", gross !== null ? formatInr(gross) : customQuoteLabel);
      setText("outSubsidy", formatInr(subsidy));
      setText("outNetCost", net !== null ? formatInr(net) : customQuoteLabel);
      setText("outMonthlyUnits", "~" + estUnits + " kWh");
      setText("outMonthlySavings", "~" + formatInr(estMonthlySavings));
      setText("outPayback", payback !== null ? "~" + payback + " " + yearsLabel : customQuoteLabel);
    };

    if (sizeInput) sizeInput.addEventListener("input", () => recalculate(false));
    [billInput, unitsInput, roofInput].forEach((el) => {
      if (el) el.addEventListener("input", () => recalculate(true));
    });
    updateSunOrb(parseInt(sizeInput?.value || "3", 10) || 3);
  }
});
