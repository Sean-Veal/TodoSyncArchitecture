//
//  TodoDatasource.swift
//  TodoSyncArchitecture
//
//  Created by Sean Veal on 6/5/26.
//

import Foundation

protocol TodoDatasource {
    func create(todo: TodoModel) async throws
    func update(todo: TodoModel) async throws
    func delete(todo: TodoModel) async throws
    func read() async throws -> [TodoModel]
}


