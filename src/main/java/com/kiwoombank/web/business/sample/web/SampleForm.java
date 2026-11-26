package com.kiwoombank.web.business.sample.web;

import jakarta.validation.constraints.NotBlank;

/** 화면 폼 바인딩 DTO입니다. REST JSON DTO와 분리하여 BindingResult와 함께 사용합니다. */
public class SampleForm {
    @NotBlank(message = "Name is required.") private String name;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
