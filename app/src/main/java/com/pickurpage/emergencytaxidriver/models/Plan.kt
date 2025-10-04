/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.models

class Plan(
    var _id: String,
    var name: String,
    var code: String,
    var validityInDays: Int,
    var price: Float,
    var currency: String,
    var currencyName: String,
    var country: String,
    var countryDialCode: Int
) {}