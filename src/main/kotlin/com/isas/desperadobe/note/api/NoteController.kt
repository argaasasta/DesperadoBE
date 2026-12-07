package com.isas.desperadobe.note.api

import com.isas.desperadobe.auth.domain.AuthenticatedUser
import com.isas.desperadobe.note.application.CreateNoteUseCase
import com.isas.desperadobe.note.application.DeleteNoteUseCase
import com.isas.desperadobe.note.application.ListNotesUseCase
import com.isas.desperadobe.note.application.UpdateNoteUseCase
import com.isas.desperadobe.note.cache.NoteListCache
import jakarta.validation.Valid
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.*

@RestController
@RequestMapping("/api/notes")
class NoteController(
  private val createNoteUseCase: CreateNoteUseCase,
  private val listNotesUseCase: ListNotesUseCase,
  private val deleteNoteUseCase: DeleteNoteUseCase,
  private val updateNoteUseCase: UpdateNoteUseCase,
  private val noteListCache: NoteListCache
) {

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  fun create(
    @AuthenticationPrincipal principal: AuthenticatedUser,
    @Valid @RequestBody request: CreateNoteRequest
  ): NoteResponse {
    val note = createNoteUseCase.execute(request.title, request.content, principal.id)
    noteListCache.evict(principal.id)
    return NoteResponse.from(note)
  }


  @GetMapping
  fun list(
    @AuthenticationPrincipal principal: AuthenticatedUser,
    @RequestParam(required = false) q: String?,
    @RequestParam(defaultValue = "0") page: Int,
    @RequestParam(defaultValue = "10") size: Int,
    @RequestParam(defaultValue = DEFAULT_SORT) sort: String,
    @RequestParam(defaultValue = "asc") dir: String,
  ): PagedNoteResponse {
    val direction = if (dir.equals("desc", ignoreCase = true)) Sort.Direction.DESC else Sort.Direction.ASC
    val sortBy = if (sort in ALLOWED_SORTS) sort else DEFAULT_SORT

    val pageable = PageRequest.of(
      page,
      size.coerceIn(1, 100),           // batas: min 1, max 100
      Sort.by(direction, sortBy),
    )

    val cacheable = q.isNullOrBlank() && page == 0 && pageable.pageSize == 10 &&
        sortBy == DEFAULT_SORT && direction == Sort.Direction.ASC

    // if there is cache return it
    if (cacheable) {
      val cachedResponse = noteListCache.get(principal.id)
      if (cachedResponse != null) {
        return cachedResponse  // Jalur 1: dari Redis. Berhenti di sini.
      }
    }

    val result = listNotesUseCase.execute(principal.id, q, pageable).map(NoteResponse::from)
    val response = PagedNoteResponse.from(result)
    if (cacheable) noteListCache.put(principal.id, response)
    return response
  }

  @PutMapping("/{id}")
  fun update(
    @PathVariable id: UUID,
    @AuthenticationPrincipal principal: AuthenticatedUser,
    @Valid @RequestBody request: UpdateNoteRequest,
  ): NoteResponse {
    val note = updateNoteUseCase.execute(id, request.title, request.content, principal.id)
    noteListCache.evict(principal.id)
    return NoteResponse.from(note)
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  fun delete(@PathVariable id: UUID, @AuthenticationPrincipal principal: AuthenticatedUser) {
    deleteNoteUseCase.execute(id, principal.id)
    noteListCache.evict(principal.id)
  }

  companion object {
    private val ALLOWED_SORTS = setOf("createdAt", "updatedAt", "title")
    private const val DEFAULT_SORT = "createdAt"
  }
}