/*
 * Copyright (c) 2022.
 * Truly Mittal
 * PICKURPAGE LLP
 */

package com.pickurpage.emergencydriver.models

data class Resource<out T>(val status: Status, val data: T?, val message: String?, val statusCode: Int?) {

    companion object {

        fun <T> success(data: T?): Resource<T> {
            return Resource(Status.SUCCESS, data, null, null)
        }

        fun <T> error(msg: String, statusCode: Int?): Resource<T> {
            return Resource(Status.ERROR, null, msg, statusCode)
        }

        fun <T> loading(): Resource<T> {
            return Resource(Status.LOADING, null, null, null)
        }

    }

}