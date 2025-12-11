package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ColumnDefinition implements Comparable<ColumnDefinition> {

    private String fieldName;
    private List<String> searchItem;
    private List<String> searchText;
    private Boolean sortAsc;
    private LocalDate dateFrom;
    private LocalDate dateTill;
    private String displayName;
    private String sortBy;
    public String subFieldName;
    public boolean lockColumn = false;
    public Integer sortOrder;
    public boolean isExport = true;
    private String appStatus;

    public boolean columnDisable = true;


    public List<String> jsonData;
    public List<Integer> searchValue;
    public List<BigDecimal> searchDecimal;

    public Long search;
    public Double rangeFrom;
    public Double rangeTo;
    public Long valueFrom;
    public Long valueTo;

    @Override
    public int compareTo(ColumnDefinition o) {
        if (this.sortOrder == null && o.getSortOrder() == null) {
            return 0;
        } else if (this.sortOrder == null && o.getSortOrder() != null) {
            return -1;
        } else if (this.sortOrder != null && o.getSortOrder() == null) {
            return 1;
        } else {
            assert this.sortOrder != null;
            return this.sortOrder.compareTo(o.getSortOrder());
        }
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public Boolean getSortAsc() {
        return sortAsc;
    }

    public void setSortAsc(Boolean sortAsc) {
        this.sortAsc = sortAsc;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getAppStatus() {
        return appStatus;
    }

    public void setAppStatus(String appStatus) {
        this.appStatus = appStatus;
    }

    public boolean isColumnDisable() {
        return columnDisable;
    }

    public void setColumnDisable(boolean columnDisable) {
        this.columnDisable = columnDisable;
    }

    public LocalDate getDateFrom() {
        return dateFrom;
    }

    public void setDateFrom(LocalDate dateFrom) {
        this.dateFrom = dateFrom;
    }

    public LocalDate getDateTill() {
        return dateTill;
    }

    public void setDateTill(LocalDate dateTill) {
        this.dateTill = dateTill;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public boolean isExport() {
        return isExport;
    }

    public void setExport(boolean export) {
        isExport = export;
    }

    public List<String> getJsonData() {
        return jsonData;
    }

    public void setJsonData(List<String> jsonData) {
        this.jsonData = jsonData;
    }

    public boolean isLockColumn() {
        return lockColumn;
    }

    public void setLockColumn(boolean lockColumn) {
        this.lockColumn = lockColumn;
    }

    public Double getRangeFrom() {
        return rangeFrom;
    }

    public void setRangeFrom(Double rangeFrom) {
        this.rangeFrom = rangeFrom;
    }

    public Double getRangeTo() {
        return rangeTo;
    }

    public void setRangeTo(Double rangeTo) {
        this.rangeTo = rangeTo;
    }

    public Long getSearch() {
        return search;
    }

    public void setSearch(Long search) {
        this.search = search;
    }

    public List<String> getSearchItem() {
        return searchItem;
    }

    public void setSearchItem(List<String> searchItem) {
        this.searchItem = searchItem;
    }

    public List<String> getSearchText() {
        return searchText;
    }

    public void setSearchText(List<String> searchText) {
        this.searchText = searchText;
    }

    public List<Integer> getSearchValue() {
        return searchValue;
    }

    public void setSearchValue(List<Integer> searchValue) {
        this.searchValue = searchValue;
    }

    public String getSubFieldName() {
        return subFieldName;
    }

    public void setSubFieldName(String subFieldName) {
        this.subFieldName = subFieldName;
    }

    public Long getValueFrom() {
        return valueFrom;
    }

    public void setValueFrom(Long valueFrom) {
        this.valueFrom = valueFrom;
    }

    public Long getValueTo() {
        return valueTo;
    }

    public List<BigDecimal> getSearchDecimal() {
        return searchDecimal;
    }

    public void setSearchDecimal(List<BigDecimal> searchDecimal) {
        this.searchDecimal = searchDecimal;
    }
}

