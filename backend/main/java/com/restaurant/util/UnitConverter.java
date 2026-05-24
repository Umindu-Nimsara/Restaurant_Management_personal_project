package com.restaurant.util;

import com.restaurant.model.Unit;

/**
 * Unit Converter Utility
 * 
 * Provides methods for converting between different measurement units.
 * Supports conversions between KG/G and L/ML.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
public class UnitConverter {

    // Conversion constants
    private static final double KG_TO_G = 1000.0;
    private static final double G_TO_KG = 0.001;
    private static final double L_TO_ML = 1000.0;
    private static final double ML_TO_L = 0.001;

    /**
     * Convert kilograms to grams
     * 
     * @param kg Kilograms
     * @return Grams
     */
    public static double convertKgToG(double kg) {
        return kg * KG_TO_G;
    }

    /**
     * Convert grams to kilograms
     * 
     * @param g Grams
     * @return Kilograms
     */
    public static double convertGToKg(double g) {
        return g * G_TO_KG;
    }

    /**
     * Convert liters to milliliters
     * 
     * @param l Liters
     * @return Milliliters
     */
    public static double convertLToMl(double l) {
        return l * L_TO_ML;
    }

    /**
     * Convert milliliters to liters
     * 
     * @param ml Milliliters
     * @return Liters
     */
    public static double convertMlToL(double ml) {
        return ml * ML_TO_L;
    }

    /**
     * Convert quantity from one unit to another
     * 
     * @param quantity Quantity to convert
     * @param fromUnit Source unit
     * @param toUnit   Target unit
     * @return Converted quantity
     * @throws IllegalArgumentException if conversion is not supported
     */
    public static double convert(double quantity, Unit fromUnit, Unit toUnit) {
        if (fromUnit == toUnit) {
            return quantity;
        }

        // Weight conversions
        if (fromUnit == Unit.KG && toUnit == Unit.G) {
            return convertKgToG(quantity);
        }
        if (fromUnit == Unit.G && toUnit == Unit.KG) {
            return convertGToKg(quantity);
        }

        // Volume conversions
        if (fromUnit == Unit.L && toUnit == Unit.ML) {
            return convertLToMl(quantity);
        }
        if (fromUnit == Unit.ML && toUnit == Unit.L) {
            return convertMlToL(quantity);
        }

        // PIECES cannot be converted
        if (fromUnit == Unit.PIECES || toUnit == Unit.PIECES) {
            throw new IllegalArgumentException(
                    String.format("Cannot convert between PIECES and %s",
                            fromUnit == Unit.PIECES ? toUnit : fromUnit));
        }

        // Cannot convert between weight and volume
        if (isWeightUnit(fromUnit) && isVolumeUnit(toUnit)) {
            throw new IllegalArgumentException(
                    String.format("Cannot convert weight unit %s to volume unit %s", fromUnit, toUnit));
        }
        if (isVolumeUnit(fromUnit) && isWeightUnit(toUnit)) {
            throw new IllegalArgumentException(
                    String.format("Cannot convert volume unit %s to weight unit %s", fromUnit, toUnit));
        }

        throw new IllegalArgumentException(
                String.format("Unsupported conversion: %s to %s", fromUnit, toUnit));
    }

    /**
     * Check if unit is a weight unit
     * 
     * @param unit Unit to check
     * @return true if weight unit (KG or G)
     */
    public static boolean isWeightUnit(Unit unit) {
        return unit == Unit.KG || unit == Unit.G;
    }

    /**
     * Check if unit is a volume unit
     * 
     * @param unit Unit to check
     * @return true if volume unit (L or ML)
     */
    public static boolean isVolumeUnit(Unit unit) {
        return unit == Unit.L || unit == Unit.ML;
    }

    /**
     * Get base unit for a given unit
     * KG for weight, L for volume, PIECES for count
     * 
     * @param unit Unit to get base for
     * @return Base unit
     */
    public static Unit getBaseUnit(Unit unit) {
        if (unit == Unit.KG || unit == Unit.G) {
            return Unit.KG;
        }
        if (unit == Unit.L || unit == Unit.ML) {
            return Unit.L;
        }
        return Unit.PIECES;
    }

    /**
     * Convert quantity to base unit
     * Converts G to KG, ML to L, keeps others as-is
     * 
     * @param quantity Quantity
     * @param unit     Current unit
     * @return Quantity in base unit
     */
    public static double convertToBaseUnit(double quantity, Unit unit) {
        Unit baseUnit = getBaseUnit(unit);
        if (unit == baseUnit) {
            return quantity;
        }
        return convert(quantity, unit, baseUnit);
    }

    /**
     * Format quantity with unit symbol
     * 
     * @param quantity Quantity
     * @param unit     Unit
     * @return Formatted string (e.g., "10.5 kg")
     */
    public static String formatQuantity(double quantity, Unit unit) {
        return String.format("%.2f %s", quantity, unit.getSymbol());
    }

    /**
     * Check if two quantities are equivalent (after conversion)
     * 
     * @param qty1  First quantity
     * @param unit1 First unit
     * @param qty2  Second quantity
     * @param unit2 Second unit
     * @return true if equivalent
     */
    public static boolean areEquivalent(double qty1, Unit unit1, double qty2, Unit unit2) {
        try {
            double baseQty1 = convertToBaseUnit(qty1, unit1);
            double baseQty2 = convertToBaseUnit(qty2, unit2);
            return Math.abs(baseQty1 - baseQty2) < 0.0001; // Allow small floating point differences
        } catch (IllegalArgumentException e) {
            return false; // Cannot compare different types
        }
    }

    /**
     * Add two quantities (converts to same unit if possible)
     * 
     * @param qty1  First quantity
     * @param unit1 First unit
     * @param qty2  Second quantity
     * @param unit2 Second unit
     * @return Result in first unit
     * @throws IllegalArgumentException if units are incompatible
     */
    public static double add(double qty1, Unit unit1, double qty2, Unit unit2) {
        if (unit1 == unit2) {
            return qty1 + qty2;
        }
        double convertedQty2 = convert(qty2, unit2, unit1);
        return qty1 + convertedQty2;
    }

    /**
     * Subtract two quantities (converts to same unit if possible)
     * 
     * @param qty1  First quantity
     * @param unit1 First unit
     * @param qty2  Second quantity
     * @param unit2 Second unit
     * @return Result in first unit
     * @throws IllegalArgumentException if units are incompatible
     */
    public static double subtract(double qty1, Unit unit1, double qty2, Unit unit2) {
        if (unit1 == unit2) {
            return qty1 - qty2;
        }
        double convertedQty2 = convert(qty2, unit2, unit1);
        return qty1 - convertedQty2;
    }
}
