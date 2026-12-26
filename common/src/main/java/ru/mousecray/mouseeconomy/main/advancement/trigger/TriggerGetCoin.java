/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.advancement.trigger;

import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.mousecray.mousecore.api.arch.content.MouseTrigger;
import ru.mousecray.mouseeconomy.main.advancement.predicate.CoinPredicate;
import ru.mousecray.mouseeconomy.main.economy.CoinValue;

public class TriggerGetCoin extends MouseTrigger<TriggerGetCoin.Instance> {
    @Override
    protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        return new Instance(getId(), player, CoinPredicate.deserialize(json.get("coin")));
    }

    public void trigger(ServerPlayer player, CoinValue value) {
        fire(player, instance -> instance.test(value));
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final CoinPredicate coin;

        public Instance(ResourceLocation criterion, ContextAwarePredicate player, CoinPredicate coin) {
            super(criterion, player);
            this.coin = coin;
        }

        public boolean test(CoinValue coin) {
            return this.coin.test(coin);
        }
    }
}