package com.example.avwsfetest.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.avwsfetest.data.local.OrderDao
import com.example.avwsfetest.data.local.OrderWithLines
import com.example.avwsfetest.util.ApiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderSummaryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val orderDao: OrderDao,
) : ViewModel() {

    private val orderId: Long = checkNotNull(savedStateHandle["orderId"])

    private val _state = MutableStateFlow<ApiState<OrderWithLines>>(ApiState.Loading)
    val state: StateFlow<ApiState<OrderWithLines>> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = ApiState.Loading
            val order = orderDao.getOrder(orderId)
            _state.value = if (order != null) {
                ApiState.Success(OrderWithLines(order, orderDao.getLines(orderId)))
            } else {
                ApiState.Error("Order not found")
            }
        }
    }
}