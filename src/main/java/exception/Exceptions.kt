package exception

open class GenericException(message: String) : RuntimeException(message)

class InvalidRequestException(message: String) : GenericException("Invalid request: $message")

class BreedNotFoundException(breed: String) : GenericException("Breed not found: $breed")