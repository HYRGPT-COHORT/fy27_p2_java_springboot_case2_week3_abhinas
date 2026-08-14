package com.its.exception;

/** Indicates that a user already exists with the supplied unique information. */
public class DuplicateUserException extends RuntimeException{

	private static final long serialVersionUID = 1L;

	public DuplicateUserException(String message) {
		super(message);
	}
}
