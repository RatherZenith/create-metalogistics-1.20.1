package com.xeli.createmetalogistics.util

import com.simibubi.create.Create
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import java.util.*

val LogisticallyLinkedBehaviour.ownerOptional: Optional<UUID>
    get() = Optional.ofNullable(
        Create.LOGISTICS.logisticsNetworks[freqId]?.owner
    )

val LogisticallyLinkedBehaviour.locked: Boolean?
    get() = Create.LOGISTICS.logisticsNetworks[freqId]?.locked