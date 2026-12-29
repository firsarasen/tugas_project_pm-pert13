package com.example.tugas_pert_13_066.util

fun formatRupiah(amount: Int): String {
    return "Rp %,d".format(amount).replace(',', '.')
}