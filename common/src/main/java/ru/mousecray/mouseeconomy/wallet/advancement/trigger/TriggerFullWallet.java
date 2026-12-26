/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.advancement.trigger;

import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.mousecray.mousecore.api.arch.content.MouseTrigger;
import ru.mousecray.mouseeconomy.wallet.advancement.predicate.WalletPredicate;
import ru.mousecray.mouseeconomy.wallet.type.WalletType;

public class TriggerFullWallet extends MouseTrigger<TriggerFullWallet.Instance> {
    @Override
    protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        return new Instance(getId(), player, WalletPredicate.deserialize(json.get("wallet")));
    }

    public void trigger(ServerPlayer player, WalletType type) {
        fire(player, instance -> instance.test(type));
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final WalletPredicate wallet;

        public Instance(ResourceLocation criterion, ContextAwarePredicate player, WalletPredicate wallet) {
            super(criterion, player);
            this.wallet = wallet;
        }

        public boolean test(WalletType wallet) {
            return this.wallet.test(wallet);
        }
    }
}