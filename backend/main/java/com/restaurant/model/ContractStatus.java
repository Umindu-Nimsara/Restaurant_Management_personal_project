package com.restaurant.model;

/**
 * Contract Status Enum
 * 
 * Represents the current status of a supplier contract.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
public enum ContractStatus {
    /**
     * Contract is currently active
     */
    ACTIVE,

    /**
     * Contract is inactive/expired
     */
    INACTIVE,

    /**
     * Contract is temporarily suspended
     */
    SUSPENDED;

    /**
     * Check if contract is currently valid for business
     */
    public boolean isValid() {
        return this == ACTIVE;
    }

    /**
     * Get display name for the status
     */
    public String getDisplayName() {
        return switch (this) {
            case ACTIVE -> "Active";
            case INACTIVE -> "Inactive";
            case SUSPENDED -> "Suspended";
        };
    }
}
