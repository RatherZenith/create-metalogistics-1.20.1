package com.xeli.createmetalogistics

import com.simibubi.create.Create
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import java.util.*

val LogisticallyLinkedBehaviour.ownerOptional: Optional<UUID>
    get() =  Optional.ofNullable(
        Create.LOGISTICS.logisticsNetworks.get(freqId)?.owner
    )