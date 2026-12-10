package com.exteragram.messenger.badges

import org.telegram.tgnet.TLObject

data class BadgeInfo(val documentId: Long)

object BadgesController {
    @JvmField
    val TRUSTED_BADGE = BadgeInfo(0L)

    @JvmStatic
    fun isTrusted(channelId: Long): Boolean = false

    @JvmStatic
    fun isTrusted(url: String?): Boolean = false

    @JvmStatic
    fun isExtera(channelId: Long): Boolean = false

    @JvmStatic
    fun getBadge(obj: TLObject?): BadgeInfo? = null
}
