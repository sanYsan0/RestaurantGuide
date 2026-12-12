package ca.gbc.comp3074.sanyoung.restaurantguide

import android.content.Context
import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri
import android.widget.Toast

fun openRestaurantDirections(context: Context, address: String) {
    if (address.isBlank()) {
        Toast.makeText(context, "Please add a restaurant address first.", Toast.LENGTH_SHORT).show()
        return
    }
    val destination = Uri.encode(address.trim())
    val navigation = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$destination"))
        .setPackage("com.google.android.apps.maps")
    try {
        context.startActivity(navigation)
        return
    } catch (_: ActivityNotFoundException) { }
    val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$destination"))
    try {
        context.startActivity(web)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Install Google Maps or a web browser to get directions.", Toast.LENGTH_LONG).show()
    }
}
