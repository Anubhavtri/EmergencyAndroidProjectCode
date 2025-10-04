package com.pickurpage.emergencytaxidriver.models

import com.pickurpage.emergencydriver.models.DriverGender
import com.pickurpage.emergencydriver.models.PostalAddress

class OrganizationModel : ArrayList<orgainzationModel2>()
    data class orgainzationModel2 (
        var _id: String?,
        var organization_name: String?,
        var address: String?,
        var phone_number: String?,
        var email: String?,
        var subdomain_prefix: String?,
        var linked_monitor: String?,
        var manager_name: String?,
        var business_type: String?,
        var language: String?,
        var page_title: String?,
        var _v: Int?,
        )
