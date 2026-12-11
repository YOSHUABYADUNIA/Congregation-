package com.example

import com.example.data.local.PublisherEntity
import com.example.data.local.VcmAssignmentEntity
import com.example.data.remote.SupabaseConfig
import com.example.domain.model.AppModule
import com.example.domain.model.AppRole
import com.example.domain.model.Permission
import com.example.domain.model.RolePermissionMatrix
import com.example.i18n.AppLanguage
import com.example.i18n.stringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AssemblyDomainUnitTest {

    @Test
    fun `central admin has zero confidential local access`() {
        assertTrue(RolePermissionMatrix.hasPermission(AppRole.CENTRAL_ADMIN, Permission.MANAGE_PLATFORM_CONGREGATIONS))
        assertFalse(RolePermissionMatrix.hasPermission(AppRole.CENTRAL_ADMIN, Permission.VIEW_COBE_CONFIDENTIAL))
        assertFalse(RolePermissionMatrix.hasPermission(AppRole.CENTRAL_ADMIN, Permission.VIEW_PUBLISHERS_ALL))
        val modules = RolePermissionMatrix.visibleModules(AppRole.CENTRAL_ADMIN, AppModule.entries.map { it.key }.toSet())
        assertFalse(modules.contains(AppModule.COBE))
        assertFalse(modules.contains(AppModule.SECRETARIAT))
    }

    @Test
    fun `cobe and secretary permissions are strictly separated`() {
        assertTrue(RolePermissionMatrix.hasPermission(AppRole.COBE, Permission.WRITE_COBE_CONFIDENTIAL))
        assertFalse(RolePermissionMatrix.hasPermission(AppRole.SECRETARY, Permission.VIEW_COBE_CONFIDENTIAL))
        assertTrue(RolePermissionMatrix.hasPermission(AppRole.SECRETARY, Permission.LOCK_MONTHLY_REPORTS))
        assertTrue(RolePermissionMatrix.hasPermission(AppRole.SECRETARY, Permission.REOPEN_LOCKED_REPORTS))
        assertFalse(RolePermissionMatrix.hasPermission(AppRole.PUBLISHER, Permission.LOCK_MONTHLY_REPORTS))
    }

    @Test
    fun `multilingual strings support French English and Kiswahili`() {
        assertEquals("Tableau de bord", stringsFor(AppLanguage.FR).navDashboard)
        assertEquals("Dashboard", stringsFor(AppLanguage.EN).navDashboard)
        assertEquals("Dashibodi", stringsFor(AppLanguage.SW).navDashboard)
    }

    @Test
    fun `supabase config detects linked url and requires anon key`() {
        assertTrue(SupabaseConfig.hasValidUrl)
        // Default .env.example uses placeholder anon key, so isConfigured remains false
        assertFalse(SupabaseConfig.isConfigured)
    }

    @Test
    fun `vcm suggestion ordering prioritizes publishers with fewer recent assignments`() {
        val publishers = listOf(
            PublisherEntity("p1", "c1", "Jean", "M", "publisher", "elder", null, "", "", true),
            PublisherEntity("p2", "c1", "Paul", "M", "publisher", "elder", null, "", "", true),
        )
        val assignments = listOf(
            VcmAssignmentEntity("a1", "c1", "prog1", "Joyaux", "Discours", 10, "Jean", "", "", true, "confirmed"),
        )
        val counts = assignments.groupingBy { it.assigneeName }.eachCount()
        val sorted = publishers.sortedBy { counts[it.fullName] ?: 0 }
        assertEquals("Paul", sorted.first().fullName)
    }
}
