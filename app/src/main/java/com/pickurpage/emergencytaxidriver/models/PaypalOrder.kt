/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.models

data class PaypalOrder(
    val subscriptionId: String,
    val id: String,
    val status: String,
    val links: ArrayList<Link>,
)

data class Link(
    val href: String,
    val rel: String,
    val method: String,
)

//
//const Order = {
//    id: '9D18747192478313A',
//    status: 'CREATED',
//    links: [
//    {
//            href: 'https://api.sandbox.paypal.com/v2/checkout/orders/9D18747192478313A',
//            rel: 'self',
//            method: 'GET',
//    },
//    {
//            href: 'https://www.sandbox.paypal.com/checkoutnow?token=9D18747192478313A',
//            rel: 'approve',
//            method: 'GET',
//    },
//    {
//            href: 'https://api.sandbox.paypal.com/v2/checkout/orders/9D18747192478313A',
//            rel: 'update',
//            method: 'PATCH',
//    },
//    {
//            href: 'https://api.sandbox.paypal.com/v2/checkout/orders/9D18747192478313A/capture',
//            rel: 'capture',
//            method: 'POST',
//    },
//    ],
//}