package com.hdulam.campuscircularuvg

data class Resource(
    val id: Int,
    val name: String,
    val category: String,
    val lender: String,
    val isAvailable: Boolean,
    val note: String?
)

fun sampleResources(): List<Resource> = listOf(
    Resource(
        id = 0,
        name = "iPad",
        category = "electronico",
        lender = "Juan",
        isAvailable = false,
        note = "Tiene apple pencil"
    ),
    Resource(
        id = 1,
        name = "Power Bank",
        category = "electronico",
        lender = "Fernanda",
        isAvailable = true,
        note = "Carga al 20%"
    ),
    Resource(
        id = 2,
        name = "Sueter",
        category = "Ropa",
        lender = "Miguel",
        isAvailable = true,
        note = null
    ),
    Resource(
        id = 3,
        name = "Proyector",
        category = "electronico",
        lender = "Mirna",
        isAvailable = true,
        note = null
    ),
    Resource(
        id = 4,
        name = "Estuche Basico",
        category = "Utiles",
        lender = "Miguel",
        isAvailable = true,
        note = null
    ),
)

fun Resource.displayNote(): String{
    return note?:"No hay datos adicionales"
}

fun filterResources(
    resources: List<Resource>,
    selectedCategory: String,
    availableOnly: Boolean
): List<Resource>{
    return resources.filter { resource ->
        val matchesCategory = selectedCategory == "Cualquiera" || resource.category == selectedCategory
        val matchesAvailability = (availableOnly && resource.isAvailable) || !availableOnly
        matchesCategory && matchesAvailability
    }
}

fun countByCategory(resources: List<Resource>): Map<String, Int>{
    return resources
        .groupBy { it.category }
        .mapValues { entry -> entry.value.size }
}