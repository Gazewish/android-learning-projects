package com.exam.waterpollution.model;

public class QuestionRecord {
    public final String uid;
    public final boolean answered;
    public final boolean isCorrect;
    public final boolean inWrongBook;
    public final int wrongCount;
    public final String userAnswer;
    public final long updatedAt;

    public QuestionRecord(
            String uid,
            boolean answered,
            boolean isCorrect,
            boolean inWrongBook,
            int wrongCount,
            String userAnswer,
            long updatedAt) {
        this.uid = uid;
        this.answered = answered;
        this.isCorrect = isCorrect;
        this.inWrongBook = inWrongBook;
        this.wrongCount = wrongCount;
        this.userAnswer = userAnswer != null ? userAnswer : "";
        this.updatedAt = updatedAt;
    }
}
