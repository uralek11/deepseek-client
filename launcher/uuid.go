package main

import (
	"crypto/md5"
	"fmt"
)

// uuidV3 mimics java.util.UUID.nameUUIDFromBytes (used for offline players).
func uuidV3(s string) string {
	h := md5.Sum([]byte(s))
	h[6] = h[6]&0x0f | 0x30
	h[8] = h[8]&0x3f | 0x80
	return fmt.Sprintf("%x-%x-%x-%x-%x", h[0:4], h[4:6], h[6:8], h[8:10], h[10:16])
}
