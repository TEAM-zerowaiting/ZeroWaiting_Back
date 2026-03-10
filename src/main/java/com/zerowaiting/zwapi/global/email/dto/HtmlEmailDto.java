package com.zerowaiting.zwapi.global.email.dto;

public record HtmlEmailDto(
    String email,
    String subject,
    String content,
    String target
) {}