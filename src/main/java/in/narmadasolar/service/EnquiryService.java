package in.narmadasolar.service;

import in.narmadasolar.dto.EnquiryFormDto;
import in.narmadasolar.model.Enquiry;
import in.narmadasolar.model.EnquiryStatus;
import in.narmadasolar.repository.EnquiryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
public class EnquiryService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.BASIC_ISO_DATE;

    private final EnquiryRepository enquiryRepository;
    private final EmailAlertService emailAlertService;

    public EnquiryService(EnquiryRepository enquiryRepository, EmailAlertService emailAlertService) {
        this.enquiryRepository = enquiryRepository;
        this.emailAlertService = emailAlertService;
    }

    @Transactional
    public Enquiry submitEnquiry(EnquiryFormDto form) {
        Enquiry enquiry = new Enquiry();
        enquiry.setReferenceNumber(generateUniqueRef());
        enquiry.setCustomerName(form.getCustomerName().trim());
        enquiry.setMobile(normalizeMobile(form.getMobile()));
        enquiry.setCityOrVillage(form.getCityOrVillage().trim());
        enquiry.setDistrict(form.getDistrict().trim());
        enquiry.setPincode(form.getPincode().trim());
        enquiry.setMonthlyBillInr(form.getMonthlyBillInr());
        enquiry.setRoofType(form.getRoofType().trim());
        enquiry.setPreferredVisitDate(form.getPreferredVisitDate());
        enquiry.setMessage(form.getMessage() != null ? form.getMessage().trim() : null);
        enquiry.setConsentGiven(form.isConsentGiven());
        enquiry.setStatus(EnquiryStatus.NEW);

        Enquiry saved = enquiryRepository.save(enquiry);
        emailAlertService.sendNewEnquiryAlert(saved);
        return saved;
    }

    public Optional<Enquiry> track(String referenceNumber, String mobile) {
        if (referenceNumber == null || mobile == null) {
            return Optional.empty();
        }
        String cleanRef = referenceNumber.trim().toUpperCase();
        String cleanMobile = normalizeMobile(mobile);
        if (cleanRef.isEmpty() || cleanMobile.length() != 10) {
            return Optional.empty();
        }
        return enquiryRepository.findByReferenceNumberIgnoreCaseAndMobile(cleanRef, cleanMobile);
    }

    public String normalizeMobile(String raw) {
        if (raw == null) return "";
        String digits = raw.replaceAll("[^0-9]", "");
        if (digits.length() == 12 && digits.startsWith("91")) {
            digits = digits.substring(2);
        } else if (digits.length() == 11 && digits.startsWith("0")) {
            digits = digits.substring(1);
        }
        return digits;
    }

    private String generateUniqueRef() {
        String datePart = LocalDate.now().format(DATE_FMT);
        for (int i = 0; i < 15; i++) {
            int suffix = 1000 + RANDOM.nextInt(9000);
            String ref = "NSH-" + datePart + "-" + suffix;
            if (!enquiryRepository.existsByReferenceNumber(ref)) {
                return ref;
            }
        }
        return "NSH-" + datePart + "-" + System.currentTimeMillis() % 100000;
    }
}
