package com.example.demo.dto;

import java.util.ArrayList;
import java.util.List;

public class ImportReport {
    private int totalRows;
    private int insertedOrUpdated;
    private int skippedRows;
    private boolean fileNotFound;
    private List<String> errors = new ArrayList<>();

    public ImportReport() {
    }

    public ImportReport(int totalRows, int insertedOrUpdated, int skippedRows, boolean fileNotFound, List<String> errors) {
        this.totalRows = totalRows;
        this.insertedOrUpdated = insertedOrUpdated;
        this.skippedRows = skippedRows;
        this.fileNotFound = fileNotFound;
        this.errors = errors == null ? new ArrayList<>() : errors;
    }

    public int getTotalRows() {
        return totalRows;
    }

    public void setTotalRows(int totalRows) {
        this.totalRows = totalRows;
    }

    public int getInsertedOrUpdated() {
        return insertedOrUpdated;
    }

    public void setInsertedOrUpdated(int insertedOrUpdated) {
        this.insertedOrUpdated = insertedOrUpdated;
    }

    public int getSkippedRows() {
        return skippedRows;
    }

    public void setSkippedRows(int skippedRows) {
        this.skippedRows = skippedRows;
    }

    public boolean isFileNotFound() {
        return fileNotFound;
    }

    public void setFileNotFound(boolean fileNotFound) {
        this.fileNotFound = fileNotFound;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void setErrors(List<String> errors) {
        this.errors = errors;
    }
}
