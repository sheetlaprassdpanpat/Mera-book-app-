val logo = ImageView(this).apply {
    setImageResource(R.drawable.logo)
    adjustViewBounds = true
    layoutParams = LinearLayout.LayoutParams(300, 300).apply {
        gravity = android.view.Gravity.CENTER_HORIZONTAL
    }
}
