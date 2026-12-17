package com.example.waitlist.exception;

/**
 * Stable error payload returned by the REST API.
 *
 * @param code machine-readable error identifier
 * @param message human-readable error description
 */
public record ApiError(String code, String message) { }
