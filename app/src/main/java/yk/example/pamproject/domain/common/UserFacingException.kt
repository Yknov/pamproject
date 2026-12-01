package yk.example.pamproject.domain.common

/**
 * Error dengan pesan yang aman dan dimaksudkan untuk dibaca pengguna.
 * Error teknis dari data source sengaja tidak dibungkus dengan ini.
 */
class UserFacingException(message: String) : IllegalArgumentException(message)
