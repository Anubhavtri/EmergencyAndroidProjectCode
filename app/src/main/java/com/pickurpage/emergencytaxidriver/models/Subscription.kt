/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.models

import java.util.*


data class Subscription(
    val order: Order?,
    val _id: String?,
    val driver: String?,
    val plan: Plan?,
    val validityInDays: Int?,
    val isActive: Boolean?,
    val startDate: Date?,
    val endDate: Date?
)

data class Order(
    val id: String?,
    val status: String?,
    val transactionId: String?,
    val payer: Payer?
)

data class Payer(
    val email_address: String?,
    val payer_id: String?
)


//{
//    order: {
//    payer: {
//        email_address: 'sb-yt0o515887604@personal.example.com',
//        payer_id: 'S73SNJQYB525A'
//},
//    id: '64449222NL456072B',
//    status: 'COMPLETED',
//    transactionId: '59M234512W434050U'
//},
//    _id: new ObjectId("6263e60999158fa61490e2d6"),
//    driver: new ObjectId("621524f237d180e8e4ca06f3"),
//    plan: {
//    _id: new ObjectId("623845e1f7ad18fd0e45dfe3"),
//    name: '30 days premium',
//    validityInDays: 30,
//    price: 100,
//    currency: 'CLP',
//    createdBy: new ObjectId("623085046f6bec39c2ca7167"),
//    createdByType: 'ADMIN',
//    createdAt: 2022-03-21T09:31:13.148Z,
//    updatedAt: 2022-04-07T14:40:14.631Z,
//    code: 'a730302',
//    __v: 0,
//    country: 'Chile',
//    countryCode: 56,
//    countryDialCode: 56,
//    currencyName: 'Peso'
//},
//    validityInDays: 30,
//    isActive: true,
//    createdAt: 2022-04-23T11:42:01.490Z,
//    updatedAt: 2022-04-23T11:42:13.277Z,
//    __v: 0,
//    startDate: 2022-04-23T11:42:13.276Z,
//    endDate: 2022-05-23T11:42:13.276Z
//}