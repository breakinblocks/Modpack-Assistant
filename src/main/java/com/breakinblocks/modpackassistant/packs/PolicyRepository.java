package com.breakinblocks.modpackassistant.packs;

import java.util.Collection;

public interface PolicyRepository {
    void modpackassistant$setSafeMode(boolean safeMode);
    Collection<String> modpackassistant$reloadOrder(Collection<String> ids);
}
