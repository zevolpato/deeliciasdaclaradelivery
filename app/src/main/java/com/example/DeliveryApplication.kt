package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.DeliveryRepository
import com.example.data.GeocodingService

class DeliveryApplication : Application() {
    
    // Banco de dados inicializado de forma lazy
    val database by lazy { AppDatabase.getDatabase(this) }
    
    // Serviço de geocodificação
    val geocodingService by lazy { GeocodingService(this) }
    
    // Repositório injetando o DAO e o Serviço de Geocodificação
    val repository by lazy { DeliveryRepository(database.deliveryDao(), geocodingService) }
}
