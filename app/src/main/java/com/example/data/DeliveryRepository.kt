package com.example.data

import kotlinx.coroutines.flow.Flow

class DeliveryRepository(
    private val deliveryDao: DeliveryDao,
    private val geocodingService: GeocodingService
) {
    // Fluxo reativo contendo todas as entregas ordenadas por timestamp decrescente
    val allDeliveries: Flow<List<DeliveryEntity>> = deliveryDao.getAllDeliveries()

    /**
     * Cadastra uma nova entrega, resolvendo as coordenadas correspondentes antes de persistir no banco.
     */
    suspend fun insertDelivery(
        clientName: String,
        street: String,
        number: String,
        city: String,
        paymentStatus: String,
        timestamp: Long = System.currentTimeMillis()
    ): Long {
        val coordinates = geocodingService.getCoordinates(street, number, city)
        val entity = DeliveryEntity(
            clientName = clientName,
            street = street,
            number = number,
            city = city,
            paymentStatus = paymentStatus,
            latitude = coordinates.first,
            longitude = coordinates.second,
            timestamp = timestamp
        )
        return deliveryDao.insertDelivery(entity)
    }

    /**
     * Deleta uma entrega específica.
     */
    suspend fun deleteDelivery(delivery: DeliveryEntity) {
        deliveryDao.deleteDelivery(delivery)
    }

    /**
     * Deleta uma entrega pelo ID.
     */
    suspend fun deleteDeliveryById(id: Int) {
        deliveryDao.deleteDeliveryById(id)
    }

    /**
     * Atualiza uma entrega existente no banco de dados.
     */
    suspend fun updateDelivery(delivery: DeliveryEntity) {
        deliveryDao.insertDelivery(delivery)
    }
}
