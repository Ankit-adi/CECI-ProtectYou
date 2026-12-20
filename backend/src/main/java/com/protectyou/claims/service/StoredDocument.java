package com.protectyou.claims.service;

public record StoredDocument(String fileName, String contentType, byte[] content) {
}
