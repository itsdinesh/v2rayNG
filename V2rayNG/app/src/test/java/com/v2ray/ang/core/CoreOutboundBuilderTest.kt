package com.v2ray.ang.core

import com.v2ray.ang.AppConfig
import com.v2ray.ang.dto.V2rayConfig.OutboundBean
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.enums.NetworkType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreOutboundBuilderTest {

    private fun tlsProfile(
        server: String?,
        path: String? = null,
        insecure: Boolean? = false,
        pin: String? = PIN,
    ): ProfileItem = ProfileItem.create(EConfigType.VLESS).apply {
        security = AppConfig.TLS
        // Skips the fragment helper, which reads MMKV settings.
        finalMask = "skip"
        this.server = server
        this.path = path
        if (path != null) network = NetworkType.WS.type
        this.insecure = insecure
        pinnedCA256 = pin
    }

    private fun buildTlsSettings(profile: ProfileItem): OutboundBean.StreamSettingsBean.TlsSettingsBean {
        val streamSettings = OutboundBean.StreamSettingsBean()
        CoreOutboundBuilder.populateTlsSettings(streamSettings, profile, null)
        return requireNotNull(streamSettings.tlsSettings)
    }

    @Test
    fun `wss path overrides an IP server and keeps the pin`() {
        val tls = buildTlsSettings(tlsProfile(IP, path = WSS_PATH))

        assertFalse(tls.allowInsecure)
        assertEquals(PIN, tls.pinnedPeerCertSha256)
    }

    @Test
    fun `domain server keeps the pin`() {
        val tls = buildTlsSettings(tlsProfile(DOMAIN))

        assertFalse(tls.allowInsecure)
        assertEquals(PIN, tls.pinnedPeerCertSha256)
    }

    @Test
    fun `IP literal server drops the pin`() {
        val tls = buildTlsSettings(tlsProfile(IP))

        assertFalse(tls.allowInsecure)
        assertNull(tls.pinnedPeerCertSha256)
    }

    @Test
    fun `insecure without a pinned CA hash is preserved`() {
        val tls = buildTlsSettings(tlsProfile(DOMAIN, insecure = true, pin = null))

        assertTrue(tls.allowInsecure)
        assertNull(tls.pinnedPeerCertSha256)
    }

    private companion object {
        const val DOMAIN = "v2.lain.vip"
        const val IP = "104.18.7.178"
        const val WSS_PATH = "wss://v2.lain.vip/5edc11b7"
        const val PIN = "91b54751c56ff15bd2059f7f293115eefae35f3a830a7db5300fa493bbd63fb1"
    }
}
