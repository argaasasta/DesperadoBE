package com.isas.desperadobe.note.application

import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper
import java.util.*

/**
 * Setup lokal: setelah masuk ke bash container Kafka, siapkan topic sebelum pengiriman pertama:
 *
 * ```bash
 * cd /opt/kafka/bin
 * ./kafka-topics.sh --bootstrap-server localhost:9092 --create --if-not-exists \
 *   --topic note-events --partitions 1 --replication-factor 1
 * ```
 *
 * Cukup sekali selama topic masih ada. `NoteCreated` adalah tipe event di dalam JSON,
 * bukan topic baru yang perlu didaftarkan.
 *
 * Dari `/opt/kafka/bin`, lihat daftar topic dan kirim satu pesan contoh (key `demo-1`):
 *
 * ```bash
 * ./kafka-topics.sh --bootstrap-server localhost:9092 --list
 * printf '%s\n' 'demo-1|{"type":"NoteCreated","noteId":"demo-1"}' | \
 *   ./kafka-console-producer.sh --bootstrap-server localhost:9092 --topic note-events \
 *     --property parse.key=true --property 'key.separator=|'
 * ```
 *
 * Baca pesan yang masih tersimpan beserta key-nya, lalu tunggu pesan baru:
 *
 * ```bash
 * ./kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic note-events \
 *   --from-beginning --property print.key=true
 * ```
 *
 * Untuk memantau hanya pesan baru, hilangkan `--from-beginning` dan jalankan consumer
 * sebelum membuat note di Postman. Tekan Ctrl+C untuk berhenti.
 */
@Service
class NoteEventPublisher(
  private val kafka: KafkaTemplate<String, String>,
  private val mapper: ObjectMapper
) {
  private val log = LoggerFactory.getLogger(javaClass)

  fun noteCreated(noteId: UUID) {
    val key = noteId.toString()
    val json = mapper.writeValueAsString(mapOf("type" to "NoteCreated", "noteId" to key))
    kafka.send("note-events", key, json).whenComplete { _, error ->
      if (error != null) log.error("Gagal mengirim NoteCreated untuk note $noteId", error)
    }
  }
}
