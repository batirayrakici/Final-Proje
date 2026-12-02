package com.example.notkoprusu.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/** Hafta 2 mimarisindeki Repository katmanı: ViewModel Firebase'i doğrudan bilmez. */
class NotRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    val uid: String? get() = auth.currentUser?.uid

    suspend fun girisYap(eposta: String, sifre: String) {
        auth.signInWithEmailAndPassword(eposta.trim(), sifre).await()
    }

    suspend fun kayitOl(eposta: String, sifre: String, bolumId: String, altDonem: String) {
        val sonuc = auth.createUserWithEmailAndPassword(eposta.trim(), sifre).await()
        val id = sonuc.user?.uid ?: error("Kullanıcı oluşturulamadı")
        db.collection("users").document(id).set(Kullanici(bolumId, altDonem)).await()
    }

    suspend fun kullaniciGetir(): Kullanici? {
        val id = uid ?: return null
        return db.collection("users").document(id).get().await().toObject(Kullanici::class.java)
    }

    fun cikis() = auth.signOut()

    /** Aynı bölümün, kullanıcının alt dönemini hedefleyen notları; en yeni üstte */
    fun notlar(bolumId: String, altDonem: String): Flow<Result<List<Not>>> = callbackFlow {
        val kayit = db.collection("notes")
            .whereEqualTo("bolumId", bolumId)
            .whereEqualTo("hedefAltDonem", altDonem)
            .orderBy("olusturmaZamani", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, hata ->
                if (hata != null) trySend(Result.failure(hata))
                else trySend(Result.success(snap?.documents?.mapNotNull { d ->
                    d.toObject(Not::class.java)?.copy(id = d.id)
                } ?: emptyList()))
            }
        awaitClose { kayit.remove() }
    }

    suspend fun notPaylas(not: Not) {
        val id = uid ?: error("Giriş yapılmamış")
        val hata = Dogrulama.notHatasi(not.dersAdi, not.hocaAdi, not.harfNotu, not.baslik, not.sayfaSayisi)
        require(hata == null) { hata ?: "" }
        db.collection("notes").add(
            not.copy(ownerUid = id, harfNotuBeyan = true, olusturmaZamani = Timestamp.now())
        ).await()
    }

    fun benimNotlarim(): Flow<Result<List<Not>>> = callbackFlow {
        val id = uid
        if (id == null) { trySend(Result.success(emptyList())); close(); return@callbackFlow }
        val kayit = db.collection("notes").whereEqualTo("ownerUid", id)
            .addSnapshotListener { snap, hata ->
                if (hata != null) trySend(Result.failure(hata))
                else trySend(Result.success(snap?.documents?.mapNotNull { d ->
                    d.toObject(Not::class.java)?.copy(id = d.id)
                } ?: emptyList()))
            }
        awaitClose { kayit.remove() }
    }

    suspend fun notSil(noteId: String) { db.collection("notes").document(noteId).delete().await() }
}
