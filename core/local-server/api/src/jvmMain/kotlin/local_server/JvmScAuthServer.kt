package local_server

interface JvmScAuthServer {
    fun startServerAndWaitForCode(
        onDataReceived: (url: String) -> Unit,
    )
}