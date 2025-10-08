import PackageDescription

let package = Package(
    name: "iosApp",
    platforms: [
        .iOS(.v14)
    ],
    products: [
        .library(
            name: "iosApp",
            targets: ["iosApp"]
        ),
    ],
    dependencies: [
        .package(url: "https://github.com/stephencelis/SQLite.swift.git", from: "0.15.0")
    ],
    targets: [
        .target(
            name: "iosApp",
            dependencies: [
                .product(name: "SQLite", package: "SQLite.swift")
            ]
        ),
    ]
)
