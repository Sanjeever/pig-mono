package com.pig4cloud.pig.common.excel.converters;

import org.apache.fesod.sheet.annotation.ExcelProperty;

public class ArrayRow {

    @ExcelProperty("名称")
    private String[] names;

    public String[] getNames() {
        return names;
    }

    public void setNames(String[] names) {
        this.names = names;
    }

}
