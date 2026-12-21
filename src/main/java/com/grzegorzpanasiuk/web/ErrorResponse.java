package com.grzegorzpanasiuk.web;

import java.time.Instant;
import java.util.List;

record ErrorResponse(Instant timestamp, int status, List<ValidationError> errors) {
}
