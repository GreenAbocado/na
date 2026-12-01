package com.na.project.domain.admin.entity;

public enum AdminStatus {
	PENDING {
		@Override
		public boolean canTransitTo(AdminStatus status) {
			return (status == REJECTED) || (status == ACTIVE);
		}
	},
	REJECTED {
		@Override
		public boolean canTransitTo(AdminStatus status) {
			return status == PENDING;
		}
	},
	INACTIVE {
		@Override
		public boolean canTransitTo(AdminStatus status) {
			return status == ACTIVE;
		}
	},
	ACTIVE {
		@Override
		public boolean canTransitTo(AdminStatus status) {
			return status == INACTIVE;
		}
	};

	public abstract boolean canTransitTo(AdminStatus status);
}
