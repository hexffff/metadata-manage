package com.hxf.lib.db.util;

import com.hxf.lib.db.constants.NamedObject;

import java.util.Comparator;

public enum NamedObjectSort
        implements Comparator<NamedObject> {

    /**
     * Alphabetical sort.
     */
    alphabetical {

        @Override
        public int compare(final NamedObject namedObject1,
                final NamedObject namedObject2) {
            return Utility.convertForComparison(namedObject1.getFullName()).compareTo(Utility.convertForComparison(namedObject2.getFullName()));
        }
    },
    /**
     * Natural sort.
     */
    natural {

        @Override
        public int compare(final NamedObject namedObject1,
                final NamedObject namedObject2) {
            return namedObject1.compareTo(namedObject2);
        }
    };

    public static NamedObjectSort getNamedObjectSort(final boolean alphabeticalSort) {
        if (alphabeticalSort) {
            return NamedObjectSort.alphabetical;
        } else {
            return NamedObjectSort.natural;
        }
    }

    /**
     * {@inheritDoc}
     * 
     * @see Comparator#compare(Object,
     *      Object)
     */
    @Override
    public abstract int compare(final NamedObject namedObject1,
            final NamedObject namedObject2);
}
