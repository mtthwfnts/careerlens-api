package com.careerlens.careerlens_api.exception;

public class CareerLensException extends RuntimeException {

	public CareerLensException(String message) {
		super(message);
	}

	public CareerLensException(String message, Throwable cause) {
		super(message, cause);
	}
}
