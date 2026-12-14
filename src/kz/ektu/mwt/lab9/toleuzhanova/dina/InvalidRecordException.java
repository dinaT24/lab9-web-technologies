package kz.ektu.mwt.lab9.toleuzhanova.dina;

// строка файла не соответствует формату ФИО;группа;балл
public class InvalidRecordException extends Exception {
    public InvalidRecordException(String message) {
        super(message);
    }
}
