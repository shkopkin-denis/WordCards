package com.example.wordcards.data.local

import com.example.wordcards.data.local.entity.WordEntity

object InitialDataProvider {

    data class SeedDeck(
        val name: String,
        val words: List<Triple<String, String, String?>>
    )

    val defaultDecks = listOf(
        SeedDeck(
            name = "Еда",
            words = listOf(
                Triple("Apple", "Яблоко", "I eat a red apple every morning."),
                Triple("Bread", "Хлеб", "Fresh bread smells wonderful."),
                Triple("Water", "Вода", "Drink a glass of water."),
                Triple("Coffee", "Кофе", "I prefer black coffee without sugar."),
                Triple("Tea", "Чай", "Would you like some green tea?"),
                Triple("Milk", "Молоко", "Add a little milk to the coffee."),
                Triple("Cheese", "Сыр", "This sandwich has cheese and tomato."),
                Triple("Meat", "Мясо", "We bought fresh meat for dinner."),
                Triple("Fish", "Рыба", "Grilled fish is very healthy."),
                Triple("Chicken", "Курица", "Roast chicken is my favorite dish."),
                Triple("Egg", "Яйцо", "I had two boiled eggs for breakfast."),
                Triple("Rice", "Рис", "Serve the curry with white rice."),
                Triple("Soup", "Суп", "Hot soup is great in winter."),
                Triple("Salad", "Салат", "She ordered a fresh vegetable salad."),
                Triple("Fruit", "Фрукты", "Buy some seasonal fruit at the market."),
                Triple("Vegetable", "Овощ", "Carrot is a healthy root vegetable."),
                Triple("Sugar", "Сахар", "Too much sugar is bad for teeth."),
                Triple("Salt", "Соль", "Pass me the salt, please."),
                Triple("Breakfast", "Завтрак", "Breakfast is the most important meal."),
                Triple("Dinner", "Ужин", "We usually have dinner at seven.")
            )
        ),
        SeedDeck(
            name = "Работа",
            words = listOf(
                Triple("Office", "Офис", "I arrive at the office at nine."),
                Triple("Meeting", "Встреча", "We have a team meeting at noon."),
                Triple("Project", "Проект", "This project must be finished by Friday."),
                Triple("Deadline", "Крайний срок", "We cannot miss the project deadline."),
                Triple("Manager", "Менеджер", "Talk to your manager about vacation."),
                Triple("Colleague", "Коллега", "My colleague helped me with the report."),
                Triple("Salary", "Зарплата", "They offered a competitive salary."),
                Triple("Contract", "Контракт", "Read the contract before signing."),
                Triple("Schedule", "Расписание", "Check your schedule for tomorrow."),
                Triple("Task", "Задача", "Complete the main task first."),
                Triple("Report", "Отчёт", "Send me the weekly sales report."),
                Triple("Client", "Клиент", "The client is happy with the result."),
                Triple("Company", "Компания", "She works for an international company."),
                Triple("Experience", "Опыт", "He has five years of work experience."),
                Triple("Interview", "Собеседование", "I have a job interview tomorrow."),
                Triple("Resume", "Резюме", "Update your resume before applying."),
                Triple("Goal", "Цель", "Our main goal is to improve quality."),
                Triple("Team", "Команда", "Our team works very efficiently."),
                Triple("Skill", "Навык", "Communication is a vital skill."),
                Triple("Success", "Успех", "Hard work is the key to success.")
            )
        ),
        SeedDeck(
            name = "Путешествия",
            words = listOf(
                Triple("Airport", "Аэропорт", "We arrived at the airport early."),
                Triple("Ticket", "Билет", "Where did you buy the train ticket?"),
                Triple("Passport", "Паспорт", "Show your passport at the border."),
                Triple("Luggage", "Багаж", "Keep your luggage close to you."),
                Triple("Hotel", "Отель", "We booked a room in a cozy hotel."),
                Triple("Flight", "Рейс", "Our flight was delayed by an hour."),
                Triple("Map", "Карта", "Let's check the city map."),
                Triple("Station", "Станция", "The bus station is around the corner."),
                Triple("Train", "Поезд", "The high-speed train leaves at ten."),
                Triple("Beach", "Пляж", "We spent the whole day on the beach."),
                Triple("Mountain", "Гора", "They climbed a high mountain."),
                Triple("City", "Город", "Paris is a very beautiful city."),
                Triple("Country", "Страна", "I want to visit a new country."),
                Triple("Street", "Улица", "Walk straight down this street."),
                Triple("Bridge", "Мост", "Cross the bridge over the river."),
                Triple("Museum", "Музей", "The history museum opens at ten."),
                Triple("Guide", "Гид", "Our tour guide spoke three languages."),
                Triple("Tourist", "Турист", "The square was full of tourists."),
                Triple("Journey", "Путешествие", "Have a safe journey home!"),
                Triple("Adventure", "Приключение", "Traveling alone is a great adventure.")
            )
        )
    )

    fun createWordEntities(deckId: Long, seedDeck: SeedDeck): List<WordEntity> {
        return seedDeck.words.map { (en, ru, ex) ->
            WordEntity(
                deckId = deckId,
                english = en,
                russian = ru,
                example = ex,
                nextReviewAt = 0L
            )
        }
    }
}
