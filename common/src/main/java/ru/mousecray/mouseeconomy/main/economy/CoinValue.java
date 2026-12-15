/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.economy;

import net.minecraft.nbt.CompoundTag;
import ru.mousecray.mousecore.api.customtype.values.number.IntegralType;
import ru.mousecray.mouseeconomy.main.economy.coin.CoinType;

import javax.annotation.Nullable;

public class CoinValue {
    private long     value;
    private CoinType type;

    private CoinValue(Number value, CoinType type) {
        this.value = value.longValue();
        this.type = type;
    }

    private CoinValue(CoinType type)                            { this.type = type; }

    public static CoinValue create(Number value, CoinType type) { return new CoinValue(value.longValue(), type); }
    public static CoinValue createSingle(CoinType type)         { return new CoinValue(1, type); }
    public static CoinValue createEmpty(CoinType type)          { return new CoinValue(type); }

    public void reset()                                         { value = 0; }

    public long getValue()                                      { return value; }
    public CoinType getType()                                   { return type; }

    public void setValue(Number value)                          { this.value = value.longValue(); }
    public void setType(CoinType type)                          { this.type = type; }

    public IntegralType asIntegralType()                        { return IntegralType.create(value); }

    public double getAsDouble()                                 { return value; }
    public int getAsInt()                                       { return (int) value; }
    public float getAsFloat()                                   { return value; }
    public byte getAsByte()                                     { return (byte) value; }
    public short getAsShort()                                   { return (short) value; }

    public boolean isLess(CoinValue value)                      { return this.value < value.value; }
    public boolean isMore(CoinValue value)                      { return this.value > value.value; }
    public boolean isEqual(CoinValue value)                     { return this.value == value.value; }
    public boolean isLessOrEqual(CoinValue value)               { return this.value <= value.value; }
    public boolean isMoreOrEqual(CoinValue value)               { return this.value >= value.value; }

    public boolean isPositive()                                 { return value > 0; }
    public boolean isNull()                                     { return value == 0; }
    public boolean isPositiveOrNull()                           { return value >= 0; }
    public boolean isNegativeOrNull()                           { return value <= 0; }

    public CoinValue add(long amount) {
        value += amount;
        return this;
    }
    public CoinValue add(CoinValue value) {
        this.value += value.value;
        return this;
    }
    public CoinValue subtract(long amount) {
        value -= amount;
        return this;
    }
    public CoinValue subtract(CoinValue value) {
        this.value -= value.value;
        return this;
    }

    public CoinValue plus(CoinValue value)     { return create(this.value + value.value, type); }
    public CoinValue minus(CoinValue value)    { return create(this.value - value.value, type); }
    public CoinValue multiply(CoinValue value) { return create(this.value * value.value, type); }
    public CoinValue divide(CoinValue value)   { return create(this.value / value.value, type); }

    public CompoundTag toNBT() {
        CompoundTag nbt = new CompoundTag();
        getType().saveToNbt(nbt, this);
        return nbt;
    }

    @Nullable
    public static CoinValue fromNBT(CompoundTag nbt) {
        return CoinType.loadFromNbt(nbt);
    }

    public CoinValue copy() { return create(value, type); }

    @SuppressWarnings({ "DuplicateBranchesInSwitch", "UnnecessaryDefault" })
    public String getFormattedValue(FormatType format) {
        return switch (format) {
            case SHORT -> CoinHelper.formatBalanceShort(value);
            case LONG -> CoinHelper.formatBalanceLong(value);
            case NORMAL -> CoinHelper.formatBalanceNormal(value);
            default -> CoinHelper.formatBalanceNormal(value);
        };
    }

    @Override public String toString() { return "x" + CoinHelper.formatBalanceNormal(value); }

    public enum FormatType {
        SHORT, NORMAL, LONG
    }
}