package edu.virginia.cs4720.caravyn

object AuthRoutes {
    val LOGIN = "login"
    val SIGNUP = "signup"
}

object MainRoutes {
    val MAP = "map"
    val CREATEPOST = "create_post"
    var ACCOUNT = "account"

    const val POST_DETAIL = "post/{postId}"
    fun postDetail(postId: String) = "post/$postId"

    const val USER_PROFILE = "user/{userId}"
    fun userProfile(userId: String) = "user/$userId"
}