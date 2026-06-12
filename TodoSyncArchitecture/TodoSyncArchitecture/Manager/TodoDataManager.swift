//
//  TodoDataManager.swift
//  TodoSyncArchitecture
//
//  Created by Sean Veal on 6/5/26.
//

import Foundation

final class TodoDataManager {
    private let localDatasource: LocalDatasource
    private let remoteDatasource: RemoteDatasource
    
    init(
        localDatasource: LocalDatasource,
        remoteDatasource: RemoteDatasource
    ) {
        self.localDatasource = localDatasource
        self.remoteDatasource = remoteDatasource
    }
    
    func initialize() async throws {
        let todos = try await remoteDatasource.read()
        for todo in todos {
            try await localDatasource.create(todo: todo)
        }
    }
    
    func read() async throws -> [TodoModel] {
        return try await remoteDatasource.read()
    }
    
    func readLocally() async throws -> [TodoModel] {
        return try await localDatasource.read()
    }
    
    func create(todo: TodoModel) async throws {
        try await localDatasource.create(todo: todo)
    }
    
    func update(todo: TodoModel) async throws {
        try await localDatasource.update(todo: todo)
    }
    
    func markAsCompleted(todo: TodoModel) async throws {
        try await localDatasource.update(todo: todo)
    }
    
    func delete(todo: TodoModel) async throws {
        try await localDatasource.delete(todo: todo)
    }
}
