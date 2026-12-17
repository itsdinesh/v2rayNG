package com.v2ray.ang.core

import com.v2ray.ang.AppConfig
import com.v2ray.ang.dto.V2rayConfig.OutboundBean
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreOutboundBuilderTest {

    private fun tlsProfile(insecure: Boolean?, pin: String?): ProfileItem =
        ProfileItem.create(EConfigType.VLESS).apply {
            security = AppConfig.TLS
            // Skips the fragment helper, which reads MMKV settings.
            finalMask = "skip"
            this.insecure = insecure
            pinnedCA256 = pin
        }

    private fun buildTlsSettings(profile: ProfileItem): OutboundBean.StreamSettingsBean.TlsSettingsBean {
        val streamSettings = OutboundBean.StreamSettingsBean()
        CoreOutboundBuilder.populateTlsSettings(streamSettings, profile, null)
        return requireNotNull(streamSettings.tlsSettings)
    }

    @Test
    fun `allowInsecure true clears pinned CA hash`() {
        val tls = buildTlsSettings(tlsProfile(insecure = true, pin = PIN))

        assertTrue(tls.allowInsecure)
        assertNull(tls.pinnedPeerCertSha256)
    }

    @Test
    fun `pinned CA hash is kept when insecure is false`() {
        val tls = buildTlsSettings(tlsProfile(insecure = false, pin = PIN))

        assertFalse(tls.allowInsecure)
        assertEquals(PIN, tls.pinnedPeerCertSha256)
    }

    @Test
    fun `allowInsecure true without pinned CA hash stays insecure`() {
        val tls = buildTlsSettings(tlsProfile(insecure = true, pin = null))

        assertTrue(tls.allowInsecure)
        assertNull(tls.pinnedPeerCertSha256)
    }

    private companion object {
        const val PIN = "91b54751c56ff15bd2059f7f293115eefae35f3a830a7db5300fa493bbd63fb1"
    }
}
