//
//  RestClient.swift
//  TodoSyncArchitecture
//
//  Created by Sean Veal on 6/5/26.
//

import Foundation

enum HTTPMethod: String {
    case GET, PUT, DELETE, PATCH
}

protocol UrlClient {
    func makeCall<T: Codable>(method: HTTPMethod, path: String?, decode: T.Type, requestObject: Encodable?) async throws -> (status: HTTPStatus, responseObject: T?)
}

enum HTTPStatus: Int {
    case Ok = 200
    case Created = 201
    case NoContent = 204
    case NotFound = 404
    case ServerError = 500
}

final class RestClient: UrlClient {
    private var rootUrl = "http://localhost:5147"
    
    func makeCall<T: Codable>(method: HTTPMethod, path: String?, decode: T.Type, requestObject: Encodable?) async throws -> (status: HTTPStatus, responseObject: T?) {
        var fullPath = rootUrl
        if let path {
            fullPath.append("/" + path)
        }
        print("fullPath: \(fullPath)")
        guard let url = URL(string: fullPath) else { throw URLError(.badURL) }
        var request = URLRequest(url: url)
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        request.httpMethod = method.rawValue
        if let requestObject {
            request.httpBody = try JSONEncoder().encode(requestObject)
        }
        
        let (data, response) = try await URLSession.shared.data(for: request)
        guard let urlResponse = response as? HTTPURLResponse, let status = HTTPStatus(
            rawValue: urlResponse.statusCode
        ) else {
            throw URLError(
                .unknown
            )
        }
        var responseObject: T?
        switch status {
        case .Ok:
            responseObject = try JSONDecoder().decode(T.self, from: data)
            break
        case .Created:
            responseObject = try JSONDecoder().decode(T.self, from: data)
            break
        default: break
        }
        
        return (status: status, responseObject: responseObject)
    }
}
