#pragma once
#include "happy/core/HappyPackageReader.hpp"
#include <string>
namespace happy {
bool extract_happy_package(const HappyPackage& package, const std::string& private_mods_directory, std::string* extracted_library_path, std::string* error = nullptr);
} // namespace happy
