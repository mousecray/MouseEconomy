/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.advancement.predicate;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.util.GsonHelper;
import ru.mousecray.mouseeconomy.wallet.type.WalletType;

import javax.annotation.Nullable;

public class WalletPredicate {
    public static final WalletPredicate ANY = new WalletPredicate(null);
    private final       WalletType      type;

    public WalletPredicate(@Nullable WalletType type) {
        this.type = type;
    }

    public boolean test(@Nullable WalletType type) {
        return this == ANY || this.type == null || this.type == type;
    }

    public static WalletPredicate deserialize(@Nullable JsonElement element) {
        if (element != null && !element.isJsonNull()) {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(element, "wallet");

            WalletType actualType = null;
            if (jsonObject.has("type")) {
                int type = GsonHelper.getAsInt(jsonObject, "type");
                actualType = type == -1 ? null : WalletType.fromID(type);
            }

            if (actualType == null) return ANY;
            return new WalletPredicate(actualType);
        }
        return ANY;
    }
}