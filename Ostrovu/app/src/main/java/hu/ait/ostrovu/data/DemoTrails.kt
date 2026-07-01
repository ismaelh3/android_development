package hu.ait.ostrovu.data

object DemoTrails {

    private val base = listOf(
        Trail(
            id = "demo_1",
            name = "Normafa Loop",
            location = "Budapest, Hungary",
            difficulty = "Easy",
            distanceKm = 3.2,
            elevationGainM = 85,
            durationHours = 1.0,
            score = 88,
            condition = "CLEAR",
            lat = 47.5048,
            lng = 18.9628,
            isDogFriendly = true,
            isChildFriendly = true
        ),
        Trail(
            id = "demo_2",
            name = "Hárs-hegy Ridge",
            location = "Budapest, Hungary",
            difficulty = "Moderate",
            distanceKm = 7.8,
            elevationGainM = 320,
            durationHours = 2.8,
            score = 82,
            condition = "CLEAR",
            lat = 47.5180,
            lng = 18.9420,
            isDogFriendly = true,
            isChildFriendly = false
        ),
        Trail(
            id = "demo_3",
            name = "Dobogókő Summit Trail",
            location = "Budapest, Hungary",
            difficulty = "Hard",
            distanceKm = 14.5,
            elevationGainM = 620,
            durationHours = 5.2,
            score = 91,
            condition = "CLEAR",
            lat = 47.7230,
            lng = 18.8990,
            isDogFriendly = false,
            isChildFriendly = false
        ),
        Trail(
            id = "demo_4",
            name = "Pilis North Traverse",
            location = "Budapest, Hungary",
            difficulty = "Expert",
            distanceKm = 22.1,
            elevationGainM = 980,
            durationHours = 8.5,
            score = 79,
            condition = "MUDDY",
            lat = 47.7710,
            lng = 18.8760,
            isDogFriendly = false,
            isChildFriendly = false
        ),
        Trail(
            id = "demo_5",
            name = "Visegrád Forest Walk",
            location = "Budapest, Hungary",
            difficulty = "Easy",
            distanceKm = 4.6,
            elevationGainM = 120,
            durationHours = 1.5,
            score = 85,
            condition = "CLEAR",
            lat = 47.7880,
            lng = 18.9870,
            isDogFriendly = true,
            isChildFriendly = true
        ),
        Trail(
            id = "demo_6",
            name = "Börzsöny High Trail",
            location = "Budapest, Hungary",
            difficulty = "Hard",
            distanceKm = 18.3,
            elevationGainM = 810,
            durationHours = 6.8,
            score = 76,
            condition = "SNOW",
            lat = 47.9140,
            lng = 18.8480,
            isDogFriendly = false,
            isChildFriendly = false
        ),
        Trail(
            id = "demo_7",
            name = "Gellért Hill Circuit",
            location = "Budapest, Hungary",
            difficulty = "Easy",
            distanceKm = 2.8,
            elevationGainM = 50,
            durationHours = 0.8,
            score = 93,
            condition = "CLEAR",
            lat = 47.4867,
            lng = 19.0508,
            isDogFriendly = true,
            isChildFriendly = true
        ),
        Trail(
            id = "demo_8",
            name = "Esztergom Riverwalk",
            location = "Budapest, Hungary",
            difficulty = "Moderate",
            distanceKm = 9.4,
            elevationGainM = 260,
            durationHours = 3.2,
            score = 84,
            condition = "CLEAR",
            lat = 47.7951,
            lng = 18.7414,
            isDogFriendly = true,
            isChildFriendly = false
        )
    )

    val all: List<Trail> = base

    fun forLocation(locationName: String): List<Trail> =
        base.map { it.copy(location = locationName) }
}
