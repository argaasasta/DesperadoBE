package com.isas.desperadobe.note.application

import org.apache.kafka.clients.consumer.ConsumerRecord
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class NoteEventConsumer {
  private val log = LoggerFactory.getLogger(javaClass)

  @KafkaListener(topics = ["note-events"])
  fun onMessage(record: ConsumerRecord<String, String>) {
    log.info(
      "Event note diterima: partition={} offset={} key={} value={}",
      record.partition(), record.offset(), record.key(), record.value(),
    )
  }
}