package com.voicecx.api;

public record ProblemDetail(String type, String title, int status, String detail, String instance) {
}
