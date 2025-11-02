package dev.meloda.shelt.common

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonNull

class FieldSerializer<T>(private val valueSerializer: KSerializer<T>) : KSerializer<Field<T>> {
    override val descriptor: SerialDescriptor = buildClassSerialDescriptor("Field")

    @OptIn(ExperimentalSerializationApi::class)
    override fun serialize(encoder: Encoder, value: Field<T>) {
        require(encoder is JsonEncoder)
        when (value) {
            is Field.Value -> encoder.json.encodeToJsonElement(valueSerializer, value.value)
                .let(encoder::encodeJsonElement)

            is Field.Null -> encoder.encodeNull()
            is Field.Missing -> {}
        }
    }

    override fun deserialize(decoder: Decoder): Field<T> {
        require(decoder is JsonDecoder)
        return when (val element = decoder.decodeJsonElement()) {
            is JsonNull -> Field.Null
            else -> Field.Value(decoder.json.decodeFromJsonElement(valueSerializer, element))
        }
    }
}
