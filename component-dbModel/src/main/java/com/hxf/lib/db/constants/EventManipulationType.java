package com.hxf.lib.db.constants;

import java.io.Serializable;

/**
 * Constraint type.
 */
public enum EventManipulationType implements Serializable {

    /**
     * Unknown
     */
    unknown,
    /**
     * Insert
     */
    insert,
    /**
     * Delete
     */
    delete,
    /**
     * Update
     */
    update;
	
	
	public static EventManipulationType valueOfFromValue(final String value) {
        for (final EventManipulationType type : EventManipulationType.values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }

        return unknown;
    }
}
