package com.leciel.design.core.data.repository

import com.leciel.design.core.common.utils.state.ApiState
import com.leciel.design.core.data.model.local.SampleModelEntity
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    fun getListData(): Flow<ApiState<List<SampleModelEntity>>>
}