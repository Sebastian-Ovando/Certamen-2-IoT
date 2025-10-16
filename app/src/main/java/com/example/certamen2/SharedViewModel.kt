package com.example.certamen2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SharedViewModel : ViewModel() {

    private val database = Firebase.database
    private val countRef = database.getReference("counter")
    private val alertsRef = database.getReference("alerts")

    private val _count = MutableStateFlow(0)
    val count: StateFlow<Int> = _count

    private val _alerts = MutableStateFlow<List<Long>>(emptyList())
    val alerts: StateFlow<List<Long>> = _alerts

    init {
        countRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val value = snapshot.getValue(Int::class.java)
                _count.value = value ?: 0
            }

            override fun onCancelled(error: DatabaseError) {

            }
        })

        alertsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val timestamps = snapshot.children.mapNotNull { it.getValue(Long::class.java) }
                _alerts.value = timestamps
            }

            override fun onCancelled(error: DatabaseError) {

            }
        })
    }

    fun increment() {
        val newCount = _count.value + 1
        if (newCount <= 10) {
            countRef.setValue(newCount)
            if (newCount == 10) {

                val timestamp = System.currentTimeMillis()
                alertsRef.push().setValue(timestamp)


                viewModelScope.launch {
                    delay(5 * 60 * 1000)

                    if (_count.value == 10) {
                        countRef.setValue(0)
                    }
                }
            }
        }
    }


    fun reset() {
        countRef.setValue(0)
    }
}
