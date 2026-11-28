package com.example.evently.data
import androidx.compose.runtime.mutableStateListOf
data class User(val name: String,val email: String, val password: String)
object UserStore {
    private  val users= mutableStateListOf(
            User("Demo","demo@evently.com","123456")
        )
    fun findByEmail(email: String): User?= users.find{
                it.email.equals(email.trim(),ignoreCase = true)
    }
    fun addUser(user: User): Boolean{
        if(findByEmail(user.email)!=null)return false
        users.add(user)
        return true
    }
    fun checkLogin(email:String, password: String): Boolean = findByEmail(email)?.password==password
    }