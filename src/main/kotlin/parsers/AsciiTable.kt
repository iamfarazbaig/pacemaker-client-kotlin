package parsers

import models.*

class AsciiTable : Parser() {
    private fun table(headers: List<String>, rows: List<List<Any?>>) {
        val data = listOf(headers) + rows.map { row -> row.map { value ->
            value.toString().map { c -> if (c.isISOControl()) ' ' else c }.joinToString("")
        } }
        val widths = headers.indices.map { i -> data.maxOf { it[i].length } }
        val separator = widths.joinToString("+", "+", "+") { "-".repeat(it + 2) }
        println(separator)
        data.forEachIndexed { index, row ->
            println(row.mapIndexed { i, value -> " " + value.padEnd(widths[i]) + " " }.joinToString("|", "|", "|"))
            if (index == 0) println(separator)
        }
        println(separator)
    }
    override fun renderUser(user: User?) {
        if (user == null) println("User not found") else { renderUsers(listOf(user)); println("ok") }
    }
    override fun renderUsers(users: Collection<User>?) {
        if (users.isNullOrEmpty()) println("No users found")
        else table(listOf("id", "firstname", "lastname", "email", "disabled", "admin"), users.map { listOf(it.id, it.firstname, it.lastname, it.email, it.disabled, it.admin) })
    }
    override fun renderFriendUsers(users: Collection<User>?) {
        if (users.isNullOrEmpty()) println("No friends")
        else table(listOf("firstname", "lastname", "email"), users.map { listOf(it.firstname, it.lastname, it.email) })
    }
    override fun renderActivity(activity: Activity?) {
        if (activity == null) println("not found") else renderActivities(listOf(activity))
    }
    override fun renderActivities(activities: Collection<Activity>?) {
        if (activities.isNullOrEmpty()) println("No activities")
        else table(listOf("id", "type", "location", "distance"), activities.map { listOf(it.id, it.type, it.location, it.distance) })
    }
    override fun renderLocations(locations: List<Location>?) {
        if (locations.isNullOrEmpty()) println("no locations found")
        else table(listOf("latitude", "longitude"), locations.map { listOf(it.latitude, it.longitude) })
    }
    override fun renderMessages(messages: Collection<Message>?) {
        if (messages.isNullOrEmpty()) println("no messages found")
        else table(listOf("message", "from", "id"), messages.map { listOf(it.message, it.from, it.id) })
    }
    override fun renderLeaders(leaders: Collection<Leader>?) {
        if (leaders.isNullOrEmpty()) println("No leader board found")
        else table(listOf("firstname", "lastname", "email", "distance"), leaders.map { listOf(it.firstname, it.lastname, it.email, it.distance) })
    }
}
