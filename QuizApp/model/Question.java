package model;

public class Question {
    public String text; // stores retrived question from database
    public String[] options; // stroes retrived options from the database
    public String answer; // stores retrived answer from database

    public Question(String text, String[] options, String answer) {
        this.text = text;
        this.options = options;
        this.answer = answer;
    }
}
