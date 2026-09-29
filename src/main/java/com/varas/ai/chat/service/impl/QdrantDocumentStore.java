package com.varas.ai.chat.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.varas.ai.auth.dto.DocumentSearchResult;
import com.varas.ai.chat.dto.DocumentChunk;
import com.varas.ai.chat.service.DocumentVectorStore;

import io.qdrant.client.ConditionFactory;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.grpc.JsonWithInt.Value;
import io.qdrant.client.grpc.Points.Condition;
import io.qdrant.client.grpc.Points.Filter;
import io.qdrant.client.grpc.Points.PointStruct;
import io.qdrant.client.grpc.Points.ScoredPoint;
import io.qdrant.client.grpc.Points.SearchPoints;
import io.qdrant.client.grpc.Points.WithPayloadSelector;

import static io.qdrant.client.PointIdFactory.id;
import static io.qdrant.client.ValueFactory.value;
import static io.qdrant.client.VectorsFactory.vectors;

@Service
public class QdrantDocumentStore implements DocumentVectorStore {

	private static final String COLLECTION_NAME = "varas_ai";

	private final QdrantClient qdrantClient;

	public QdrantDocumentStore() {

		this.qdrantClient = new QdrantClient(QdrantGrpcClient.newBuilder("localhost", 6334, false).build());
	}

	@Override
	public void saveBatch(Long documentId, Long userId, List<DocumentChunk> chunks, List<float[]> embeddings) {

		if (chunks == null || embeddings == null) {
			throw new IllegalArgumentException("Chunks and embeddings cannot be null");
		}

		if (chunks.size() != embeddings.size()) {
			throw new IllegalArgumentException("Chunks count and embeddings count must match");
		}

		if (chunks.isEmpty()) {
			return;
		}

		List<PointStruct> points = new ArrayList<>(chunks.size());

		for (int i = 0; i < chunks.size(); i++) {

			DocumentChunk chunk = chunks.get(i);
			float[] embedding = embeddings.get(i);

			if (embedding == null || embedding.length == 0) {
				throw new IllegalArgumentException("Embedding cannot be null or empty for chunk " + chunk.chunkIndex());
			}

			/*
			 * Deterministic point ID.
			 *
			 * Example: documentId = 101 chunkIndex = 5
			 *
			 * Point ID = 101000005
			 */
			long pointId = createPointId(documentId, chunk.chunkIndex());

			PointStruct point = PointStruct.newBuilder().setId(id(pointId)).setVectors(vectors(embedding))
					.putAllPayload(Map.of("documentId", value(documentId), "userId", value(userId), "fileName",
							value(chunk.fileName()), "chunkIndex", value(chunk.chunkIndex()), "pageNumber",
							value(chunk.pageNumber()), "contentType", value(chunk.contentType()), "content",
							value(chunk.content())))
					.build();

			points.add(point);
		}

		try {
			qdrantClient.upsertAsync(COLLECTION_NAME, points).get();

		} catch (Exception e) {

			throw new RuntimeException("Failed to store document chunks in Qdrant. " + "documentId=" + documentId, e);
		}
	}

	private long createPointId(Long documentId, int chunkIndex) {

		return documentId * 1_000_000L + chunkIndex;
	}

	@Override
	public List<DocumentSearchResult> search(Long userId, List<Long> documentIds, float[] queryEmbedding, int topK) {
		if (userId == null) {
			throw new IllegalArgumentException("User Id can not bu null.");
		}

		if (documentIds == null || documentIds.isEmpty()) {
			return List.of();
		}

		if (queryEmbedding == null || queryEmbedding.length == 0) {
			throw new IllegalArgumentException("Query embedding can not be empty.");
		}

		if (topK <= 0) {
			throw new IllegalArgumentException("topK must be greater than zero");
		}

		try {
			Filter filter = buildSearchFilter(userId, documentIds);

			SearchPoints searchPoints = SearchPoints.newBuilder().setCollectionName(COLLECTION_NAME)
					.addAllVector(toFloatList(queryEmbedding)).setFilter(filter).setLimit(topK)
					.setWithPayload(WithPayloadSelector.newBuilder().setEnable(true).build()).build();

			List<ScoredPoint> points = qdrantClient.searchAsync(searchPoints).get();

			return points.stream().map(this::toSearchResult).toList();
		} catch (Exception e) {
			throw new RuntimeException("Failed to search document vectors in Qdrant", e);
		}

	}

	private DocumentSearchResult toSearchResult(ScoredPoint point) {

		Map<String, Value> payload = point.getPayloadMap();

		return new DocumentSearchResult(point.getScore(), getLong(payload, "documentId"),
				getString(payload, "fileName"), getInt(payload, "chunkIndex"), getInt(payload, "pageNumber"),
				getString(payload, "content"));
	}

	private Long getLong(Map<String, Value> payload, String key) {

		Value value = payload.get(key);

		if (value == null) {
			return null;
		}

		return value.getIntegerValue();
	}

	private Integer getInt(Map<String, Value> payload, String key) {

		Value value = payload.get(key);

		if (value == null) {
			return null;
		}

		return (int) value.getIntegerValue();
	}

	private String getString(Map<String, Value> payload, String key) {

		Value value = payload.get(key);

		if (value == null) {
			return null;
		}

		return value.getStringValue();
	}

	private List<Float> toFloatList(float[] embedding) {
		List<Float> result = new ArrayList<>(embedding.length);

		for (float value : embedding) {
			result.add(value);
		}

		return result;
	}

	private Filter buildSearchFilter(Long userId, List<Long> documentIds) {

		Filter.Builder documentFilter = Filter.newBuilder();

		for (Long documentId : documentIds) {
			documentFilter.addShould(ConditionFactory.match("documentId", documentId));
		}

		return Filter.newBuilder().addMust(ConditionFactory.match("userId", userId))
				.addMust(Condition.newBuilder().setFilter(documentFilter.build()).build()).build();
	}

}
