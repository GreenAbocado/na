package com.na.project.domain.admin.entity;

public enum AdminRole {
	CS, OPERATOR, SUPER;

	public boolean isChangeable() {
		return this != SUPER;
	}
}