package in.narmadasolar.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "faqs")
public class Faq {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 350)
    @Column(name = "question_en", nullable = false, length = 350)
    private String questionEn;

    @NotBlank
    @Size(max = 350)
    @Column(name = "question_hi", nullable = false, length = 350)
    private String questionHi;

    @NotBlank
    @Column(name = "answer_en", nullable = false, columnDefinition = "TEXT")
    private String answerEn;

    @NotBlank
    @Column(name = "answer_hi", nullable = false, columnDefinition = "TEXT")
    private String answerHi;

    @NotBlank
    @Size(max = 60)
    @Column(nullable = false, length = 60)
    private String category = "GENERAL";

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    @Column(nullable = false)
    private Boolean active = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getQuestionEn() { return questionEn; }
    public void setQuestionEn(String questionEn) { this.questionEn = questionEn; }

    public String getQuestionHi() { return questionHi; }
    public void setQuestionHi(String questionHi) { this.questionHi = questionHi; }

    public String getAnswerEn() { return answerEn; }
    public void setAnswerEn(String answerEn) { this.answerEn = answerEn; }

    public String getAnswerHi() { return answerHi; }
    public void setAnswerHi(String answerHi) { this.answerHi = answerHi; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
