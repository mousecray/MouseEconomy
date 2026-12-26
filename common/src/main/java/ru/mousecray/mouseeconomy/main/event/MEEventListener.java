/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.event;

import ru.mousecray.mousecore.api.arch.event.MouseEventListener;

public interface MEEventListener extends MouseEventListener {
    default void onCoinDrop(CoinDropEvent event) { }
}